/*Given an integer array nums, return true if there exists a triple of indices (i, j, k) such that i < j < k and nums[i] < nums[j] < nums[k]. If no such indices exists, return false.



Example 1:

Input: nums = [1,2,3,4,5]
Output: true
Explanation: Any triplet where i < j < k is valid.
Example 2:

Input: nums = [5,4,3,2,1]
Output: false
Explanation: No triplet exists.
        Example 3:

Input: nums = [2,1,5,0,4,6]
Output: true
Explanation: One of the valid triplet is (1, 4, 5), because nums[1] == 1 < nums[4] == 4 < nums[5] == 6.


Constraints:

        1 <= nums.length <= 5 * 105
        -231 <= nums[i] <= 231 - 1


Follow up: Could you implement a solution that runs in O(n) time complexity and O(1) space complexity?*/
public class IncreasingTriplet {
    public boolean increasingTriplet(int[] nums) {
        boolean isValidTriplet = false;
        for(int p1=0; p1 < nums.length; p1++) {
            for (int p2 = p1 + 1; p2 < nums.length; p2++) {
            if (nums[p2] > nums[p1]) {
                for (int p3 = p2 + 1; p3 < nums.length; p3++) {
                    if (nums[p3] > nums[p2]) {
                        isValidTriplet = true;
                        break;
                    }

                }

            }
        }

        }
        return isValidTriplet;
    }


}
